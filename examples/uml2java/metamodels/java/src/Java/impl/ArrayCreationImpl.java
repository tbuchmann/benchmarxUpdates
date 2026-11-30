/**
 */
package Java.impl;

import Java.ArrayCreation;
import Java.ArrayInitializer;
import Java.Expression;
import Java.JavaPackage;
import Java.Type;

import java.util.Collection;

import org.eclipse.emf.common.notify.Notification;
import org.eclipse.emf.common.notify.NotificationChain;

import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.InternalEObject;

import org.eclipse.emf.ecore.impl.ENotificationImpl;

import org.eclipse.emf.ecore.util.EObjectContainmentEList;
import org.eclipse.emf.ecore.util.InternalEList;

/**
 * <!-- begin-user-doc -->
 * An implementation of the model object '<em><b>Array Creation</b></em>'.
 * <!-- end-user-doc -->
 * <p>
 * The following features are implemented:
 * </p>
 * <ul>
 *   <li>{@link Java.impl.ArrayCreationImpl#getComponentType <em>Component Type</em>}</li>
 *   <li>{@link Java.impl.ArrayCreationImpl#getDimensions <em>Dimensions</em>}</li>
 *   <li>{@link Java.impl.ArrayCreationImpl#getDimensionExpressions <em>Dimension Expressions</em>}</li>
 *   <li>{@link Java.impl.ArrayCreationImpl#getArrayInitializer <em>Array Initializer</em>}</li>
 * </ul>
 *
 * @generated
 */
public class ArrayCreationImpl extends ExpressionImpl implements ArrayCreation {
	/**
	 * The cached value of the '{@link #getComponentType() <em>Component Type</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getComponentType()
	 * @generated
	 * @ordered
	 */
	protected Type componentType;

	/**
	 * The default value of the '{@link #getDimensions() <em>Dimensions</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getDimensions()
	 * @generated
	 * @ordered
	 */
	protected static final int DIMENSIONS_EDEFAULT = 1;

	/**
	 * The cached value of the '{@link #getDimensions() <em>Dimensions</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getDimensions()
	 * @generated
	 * @ordered
	 */
	protected int dimensions = DIMENSIONS_EDEFAULT;

	/**
	 * The cached value of the '{@link #getDimensionExpressions() <em>Dimension Expressions</em>}' containment reference list.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getDimensionExpressions()
	 * @generated
	 * @ordered
	 */
	protected EList<Expression> dimensionExpressions;

	/**
	 * The cached value of the '{@link #getArrayInitializer() <em>Array Initializer</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @see #getArrayInitializer()
	 * @generated
	 * @ordered
	 */
	protected ArrayInitializer arrayInitializer;

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	protected ArrayCreationImpl() {
		super();
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	protected EClass eStaticClass() {
		return JavaPackage.Literals.ARRAY_CREATION;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Type getComponentType() {
		return componentType;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public NotificationChain basicSetComponentType(Type newComponentType, NotificationChain msgs) {
		Type oldComponentType = componentType;
		componentType = newComponentType;
		if (eNotificationRequired()) {
			ENotificationImpl notification = new ENotificationImpl(this, Notification.SET, JavaPackage.ARRAY_CREATION__COMPONENT_TYPE, oldComponentType, newComponentType);
			if (msgs == null) msgs = notification; else msgs.add(notification);
		}
		return msgs;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setComponentType(Type newComponentType) {
		if (newComponentType != componentType) {
			NotificationChain msgs = null;
			if (componentType != null)
				msgs = ((InternalEObject)componentType).eInverseRemove(this, EOPPOSITE_FEATURE_BASE - JavaPackage.ARRAY_CREATION__COMPONENT_TYPE, null, msgs);
			if (newComponentType != null)
				msgs = ((InternalEObject)newComponentType).eInverseAdd(this, EOPPOSITE_FEATURE_BASE - JavaPackage.ARRAY_CREATION__COMPONENT_TYPE, null, msgs);
			msgs = basicSetComponentType(newComponentType, msgs);
			if (msgs != null) msgs.dispatch();
		}
		else if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, JavaPackage.ARRAY_CREATION__COMPONENT_TYPE, newComponentType, newComponentType));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public int getDimensions() {
		return dimensions;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setDimensions(int newDimensions) {
		int oldDimensions = dimensions;
		dimensions = newDimensions;
		if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, JavaPackage.ARRAY_CREATION__DIMENSIONS, oldDimensions, dimensions));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public EList<Expression> getDimensionExpressions() {
		if (dimensionExpressions == null) {
			dimensionExpressions = new EObjectContainmentEList<Expression>(Expression.class, this, JavaPackage.ARRAY_CREATION__DIMENSION_EXPRESSIONS);
		}
		return dimensionExpressions;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public ArrayInitializer getArrayInitializer() {
		return arrayInitializer;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	public NotificationChain basicSetArrayInitializer(ArrayInitializer newArrayInitializer, NotificationChain msgs) {
		ArrayInitializer oldArrayInitializer = arrayInitializer;
		arrayInitializer = newArrayInitializer;
		if (eNotificationRequired()) {
			ENotificationImpl notification = new ENotificationImpl(this, Notification.SET, JavaPackage.ARRAY_CREATION__ARRAY_INITIALIZER, oldArrayInitializer, newArrayInitializer);
			if (msgs == null) msgs = notification; else msgs.add(notification);
		}
		return msgs;
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public void setArrayInitializer(ArrayInitializer newArrayInitializer) {
		if (newArrayInitializer != arrayInitializer) {
			NotificationChain msgs = null;
			if (arrayInitializer != null)
				msgs = ((InternalEObject)arrayInitializer).eInverseRemove(this, EOPPOSITE_FEATURE_BASE - JavaPackage.ARRAY_CREATION__ARRAY_INITIALIZER, null, msgs);
			if (newArrayInitializer != null)
				msgs = ((InternalEObject)newArrayInitializer).eInverseAdd(this, EOPPOSITE_FEATURE_BASE - JavaPackage.ARRAY_CREATION__ARRAY_INITIALIZER, null, msgs);
			msgs = basicSetArrayInitializer(newArrayInitializer, msgs);
			if (msgs != null) msgs.dispatch();
		}
		else if (eNotificationRequired())
			eNotify(new ENotificationImpl(this, Notification.SET, JavaPackage.ARRAY_CREATION__ARRAY_INITIALIZER, newArrayInitializer, newArrayInitializer));
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public NotificationChain eInverseRemove(InternalEObject otherEnd, int featureID, NotificationChain msgs) {
		switch (featureID) {
			case JavaPackage.ARRAY_CREATION__COMPONENT_TYPE:
				return basicSetComponentType(null, msgs);
			case JavaPackage.ARRAY_CREATION__DIMENSION_EXPRESSIONS:
				return ((InternalEList<?>)getDimensionExpressions()).basicRemove(otherEnd, msgs);
			case JavaPackage.ARRAY_CREATION__ARRAY_INITIALIZER:
				return basicSetArrayInitializer(null, msgs);
		}
		return super.eInverseRemove(otherEnd, featureID, msgs);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public Object eGet(int featureID, boolean resolve, boolean coreType) {
		switch (featureID) {
			case JavaPackage.ARRAY_CREATION__COMPONENT_TYPE:
				return getComponentType();
			case JavaPackage.ARRAY_CREATION__DIMENSIONS:
				return getDimensions();
			case JavaPackage.ARRAY_CREATION__DIMENSION_EXPRESSIONS:
				return getDimensionExpressions();
			case JavaPackage.ARRAY_CREATION__ARRAY_INITIALIZER:
				return getArrayInitializer();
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
			case JavaPackage.ARRAY_CREATION__COMPONENT_TYPE:
				setComponentType((Type)newValue);
				return;
			case JavaPackage.ARRAY_CREATION__DIMENSIONS:
				setDimensions((Integer)newValue);
				return;
			case JavaPackage.ARRAY_CREATION__DIMENSION_EXPRESSIONS:
				getDimensionExpressions().clear();
				getDimensionExpressions().addAll((Collection<? extends Expression>)newValue);
				return;
			case JavaPackage.ARRAY_CREATION__ARRAY_INITIALIZER:
				setArrayInitializer((ArrayInitializer)newValue);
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
			case JavaPackage.ARRAY_CREATION__COMPONENT_TYPE:
				setComponentType((Type)null);
				return;
			case JavaPackage.ARRAY_CREATION__DIMENSIONS:
				setDimensions(DIMENSIONS_EDEFAULT);
				return;
			case JavaPackage.ARRAY_CREATION__DIMENSION_EXPRESSIONS:
				getDimensionExpressions().clear();
				return;
			case JavaPackage.ARRAY_CREATION__ARRAY_INITIALIZER:
				setArrayInitializer((ArrayInitializer)null);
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
			case JavaPackage.ARRAY_CREATION__COMPONENT_TYPE:
				return componentType != null;
			case JavaPackage.ARRAY_CREATION__DIMENSIONS:
				return dimensions != DIMENSIONS_EDEFAULT;
			case JavaPackage.ARRAY_CREATION__DIMENSION_EXPRESSIONS:
				return dimensionExpressions != null && !dimensionExpressions.isEmpty();
			case JavaPackage.ARRAY_CREATION__ARRAY_INITIALIZER:
				return arrayInitializer != null;
		}
		return super.eIsSet(featureID);
	}

	/**
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @generated
	 */
	@Override
	public String toString() {
		if (eIsProxy()) return super.toString();

		StringBuilder result = new StringBuilder(super.toString());
		result.append(" (dimensions: ");
		result.append(dimensions);
		result.append(')');
		return result.toString();
	}

} //ArrayCreationImpl
