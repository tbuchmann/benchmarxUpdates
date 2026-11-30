/**
 */
package Uml.impl;

import Uml.Association;
import Uml.Property;
import Uml.UmlPackage;

import java.util.Collection;

import org.eclipse.emf.common.notify.Notification;
import org.eclipse.emf.common.notify.NotificationChain;

import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.InternalEObject;

import org.eclipse.emf.ecore.impl.ENotificationImpl;

import org.eclipse.emf.ecore.util.EObjectResolvingEList;
import org.eclipse.emf.ecore.util.EObjectWithInverseResolvingEList;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.ecore.util.InternalEList;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Association</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link Uml.impl.AssociationImpl#getMemberEnds <em>Member Ends</em>}</li>
 *   <li>{@link Uml.impl.AssociationImpl#getNavigableOwnedEnds <em>Navigable Owned Ends</em>}</li>
 *   <li>{@link Uml.impl.AssociationImpl#getOwningClass <em>Owning Class</em>}</li>
 * </ul>
 *
 * @generated
 */
public class AssociationImpl extends RelationshipImpl implements Association {
	/**
	 * The cached value of the '{@link #getMemberEnds() <em>Member Ends</em>}' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getMemberEnds()
	 * @generated
	 * @ordered
	 */
	protected EList<Property> memberEnds;

	/**
	 * The cached value of the '{@link #getNavigableOwnedEnds() <em>Navigable Owned Ends</em>}' reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getNavigableOwnedEnds()
	 * @generated
	 * @ordered
	 */
	protected EList<Property> navigableOwnedEnds;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected AssociationImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return UmlPackage.Literals.ASSOCIATION;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<Property> getMemberEnds() {
		if (memberEnds == null) {
			memberEnds = new EObjectWithInverseResolvingEList<Property>(Property.class, this, UmlPackage.ASSOCIATION__MEMBER_ENDS, UmlPackage.PROPERTY__ASSOCIATION);
		}
		return memberEnds;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<Property> getNavigableOwnedEnds() {
		if (navigableOwnedEnds == null) {
			navigableOwnedEnds = new EObjectResolvingEList<Property>(Property.class, this, UmlPackage.ASSOCIATION__NAVIGABLE_OWNED_ENDS);
		}
		return navigableOwnedEnds;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Uml.Class getOwningClass() {
		if (eContainerFeatureID() != UmlPackage.ASSOCIATION__OWNING_CLASS) return null;
		return (Uml.Class)eInternalContainer();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public NotificationChain basicSetOwningClass(Uml.Class newOwningClass, NotificationChain msgs) {
		msgs = eBasicSetContainer((InternalEObject)newOwningClass, UmlPackage.ASSOCIATION__OWNING_CLASS, msgs);
		return msgs;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setOwningClass(Uml.Class newOwningClass) {
		if (newOwningClass != eInternalContainer() || (eContainerFeatureID() != UmlPackage.ASSOCIATION__OWNING_CLASS && newOwningClass != null)) {
			if (EcoreUtil.isAncestor(this, newOwningClass))
				throw new IllegalArgumentException("Recursive containment not allowed for " + toString());
			NotificationChain msgs = null;
			if (eInternalContainer() != null)
				msgs = eBasicRemoveFromContainer(msgs);
			if (newOwningClass != null)
				msgs = ((InternalEObject)newOwningClass).eInverseAdd(this, UmlPackage.CLASS__OWNED_ASSOCIATIONS, Uml.Class.class, msgs);
			msgs = basicSetOwningClass(newOwningClass, msgs);
			if (msgs != null) msgs.dispatch();
		}
		else if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, UmlPackage.ASSOCIATION__OWNING_CLASS, newOwningClass, newOwningClass));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@SuppressWarnings("unchecked")
	@Override
	public NotificationChain eInverseAdd(InternalEObject otherEnd, int featureID, NotificationChain msgs) {
		switch (featureID) {
			case UmlPackage.ASSOCIATION__MEMBER_ENDS:
				return ((InternalEList<InternalEObject>)(InternalEList<?>)getMemberEnds()).basicAdd(otherEnd, msgs);
			case UmlPackage.ASSOCIATION__OWNING_CLASS:
				if (eInternalContainer() != null)
					msgs = eBasicRemoveFromContainer(msgs);
				return basicSetOwningClass((Uml.Class)otherEnd, msgs);
		}
		return super.eInverseAdd(otherEnd, featureID, msgs);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public NotificationChain eInverseRemove(InternalEObject otherEnd, int featureID, NotificationChain msgs) {
		switch (featureID) {
			case UmlPackage.ASSOCIATION__MEMBER_ENDS:
				return ((InternalEList<?>)getMemberEnds()).basicRemove(otherEnd, msgs);
			case UmlPackage.ASSOCIATION__OWNING_CLASS:
				return basicSetOwningClass(null, msgs);
		}
		return super.eInverseRemove(otherEnd, featureID, msgs);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public NotificationChain eBasicRemoveFromContainerFeature(NotificationChain msgs) {
		switch (eContainerFeatureID()) {
			case UmlPackage.ASSOCIATION__OWNING_CLASS:
				return eInternalContainer().eInverseRemove(this, UmlPackage.CLASS__OWNED_ASSOCIATIONS, Uml.Class.class, msgs);
		}
		return super.eBasicRemoveFromContainerFeature(msgs);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Object eGet(int featureID, boolean resolve, boolean coreType) {
		switch (featureID) {
			case UmlPackage.ASSOCIATION__MEMBER_ENDS:
				return getMemberEnds();
			case UmlPackage.ASSOCIATION__NAVIGABLE_OWNED_ENDS:
				return getNavigableOwnedEnds();
			case UmlPackage.ASSOCIATION__OWNING_CLASS:
				return getOwningClass();
		}
		return super.eGet(featureID, resolve, coreType);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@SuppressWarnings("unchecked")
	@Override
	public void eSet(int featureID, Object newValue) {
		switch (featureID) {
			case UmlPackage.ASSOCIATION__MEMBER_ENDS:
				getMemberEnds().clear();
				getMemberEnds().addAll((Collection<? extends Property>)newValue);
				return;
			case UmlPackage.ASSOCIATION__NAVIGABLE_OWNED_ENDS:
				getNavigableOwnedEnds().clear();
				getNavigableOwnedEnds().addAll((Collection<? extends Property>)newValue);
				return;
			case UmlPackage.ASSOCIATION__OWNING_CLASS:
				setOwningClass((Uml.Class)newValue);
				return;
		}
		super.eSet(featureID, newValue);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void eUnset(int featureID) {
		switch (featureID) {
			case UmlPackage.ASSOCIATION__MEMBER_ENDS:
				getMemberEnds().clear();
				return;
			case UmlPackage.ASSOCIATION__NAVIGABLE_OWNED_ENDS:
				getNavigableOwnedEnds().clear();
				return;
			case UmlPackage.ASSOCIATION__OWNING_CLASS:
				setOwningClass((Uml.Class)null);
				return;
		}
		super.eUnset(featureID);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public boolean eIsSet(int featureID) {
		switch (featureID) {
			case UmlPackage.ASSOCIATION__MEMBER_ENDS:
				return memberEnds != null && !memberEnds.isEmpty();
			case UmlPackage.ASSOCIATION__NAVIGABLE_OWNED_ENDS:
				return navigableOwnedEnds != null && !navigableOwnedEnds.isEmpty();
			case UmlPackage.ASSOCIATION__OWNING_CLASS:
				return getOwningClass() != null;
		}
		return super.eIsSet(featureID);
	}

} //AssociationImpl
