/**
 */
package Java;

import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EObject;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Annotation</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Java.Annotation#getType <em>Type</em>}</li>
 *   <li>{@link Java.Annotation#getValues <em>Values</em>}</li>
 * </ul>
 *
 * @see Java.JavaPackage#getAnnotation()
 * @model
 * @generated
 */
public interface Annotation extends EObject {
	/**
	 * Returns the value of the '<em><b>Type</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Type</em>' containment reference.
	 * @see #setType(ClassOrInterfaceType)
	 * @see Java.JavaPackage#getAnnotation_Type()
	 * @model containment="true" required="true"
	 * @generated
	 */
	ClassOrInterfaceType getType();

	/**
	 * Sets the value of the '{@link Java.Annotation#getType <em>Type</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Type</em>' containment reference.
	 * @see #getType()
	 * @generated
	 */
	void setType(ClassOrInterfaceType value);

	/**
	 * Returns the value of the '<em><b>Values</b></em>' containment reference list.
	 * The list contents are of type {@link Java.AnnotationValuePair}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Values</em>' containment reference list.
	 * @see Java.JavaPackage#getAnnotation_Values()
	 * @model containment="true"
	 * @generated
	 */
	EList<AnnotationValuePair> getValues();

} // Annotation
